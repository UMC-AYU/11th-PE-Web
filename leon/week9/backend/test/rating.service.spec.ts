import { HttpStatus } from '@nestjs/common';
import { Test, TestingModule } from '@nestjs/testing';
import { getRepositoryToken } from '@nestjs/typeorm';
import { Member } from '../src/entity/member.entity';
import { Rating } from '../src/entity/rating.entity';
import { RatingService } from '../src/service/rating.service';

describe('RatingService', () => {
  const ratingRepository = { exists: jest.fn(), findOne: jest.fn(), save: jest.fn() };
  const memberRepository = { findOneBy: jest.fn() };
  let module: TestingModule;
  let service: RatingService;

  beforeAll(async () => {
    module = await Test.createTestingModule({
      providers: [
        RatingService,
        { provide: getRepositoryToken(Rating), useValue: ratingRepository },
        { provide: getRepositoryToken(Member), useValue: memberRepository },
      ],
    }).compile();
    service = module.get(RatingService);
  });

  beforeEach(() => {
    jest.resetAllMocks();
  });

  afterAll(async () => {
    await module.close();
  });

  it('rejects a duplicate rating for the same member and movie with 409 and RATING409_1', async () => {
    const memberId = 1;
    const rating = { movieId: 550, score: 5, review: '좋았어요.' };
    memberRepository.findOneBy.mockResolvedValue({ memberId });
    ratingRepository.exists.mockResolvedValue(true);

    await expect(service.createRating(memberId, rating)).rejects.toMatchObject({
      status: HttpStatus.CONFLICT,
      code: 'RATING409_1',
    });
    expect(ratingRepository.exists).toHaveBeenCalledWith({
      where: { member: { memberId }, movieId: rating.movieId },
    });
    expect(ratingRepository.save).not.toHaveBeenCalled();
  });

  it('rejects updating another member’s rating with 403 and RATING403_1', async () => {
    const ratingId = 10;
    const ownerId = 1;
    const requesterId = 2;
    ratingRepository.findOne.mockResolvedValue({ ratingId, member: { memberId: ownerId } });

    await expect(service.updateRating(requesterId, ratingId, { score: 4 })).rejects.toMatchObject({
      status: HttpStatus.FORBIDDEN,
      code: 'RATING403_1',
    });
    expect(ratingRepository.save).not.toHaveBeenCalled();
  });
});
